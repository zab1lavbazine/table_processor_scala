package serviceBuilder

import config.Config
import facade.builder.TableProcessorBuilder
import printer.builder.PrinterBuilder
import reader.builder.ReaderBuilder
import serviceBuilder.chain.{DefaultSequenceChain, ServiceChain}

abstract class BServiceBuilder extends ServiceBuilder